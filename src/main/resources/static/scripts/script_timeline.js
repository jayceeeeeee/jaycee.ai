const graph_timeline = document.getElementById('graph_timeline');
//some variables for rectangle visualization
/*const size_letter_w = 13;
const size_letter_h = 45;*/
/*
//default:*/
const size_letter_w = 9;
const size_letter_h = 30;

function display_timeline(data_timeline) {
	// Initialize arrays for x and y coordinates and text labels
	graph_timeline.innerHTML = "";
	var x = [];
	var y = [];
	var labels = [];
	//for each doc
	for (let i = 0; i < data_timeline.length; i++) {
		// Get the current document
		var doc = data_timeline[i];
		// Find the index of the document that matches the left ensemble ID
		var leftIndex = -1;
		for (var j = 0; j < i; j++) {
			if (data_timeline[j]['ensemble_middle.id'] == doc['ensemble_left.id']) {
			  leftIndex = j;
			  break;
			}
		}
		// Determine the x position of the rectangle based on the position of the left ensemble
		var xPos = leftIndex >= 0 ? x[leftIndex] + labels[leftIndex].length+2 : 0;
		// Determine the y position of the rectangle based on the position of the left ensemble and also other overlapping elements
		var yPos = leftIndex >= 0 ? y[leftIndex] : 0;
		for (var k = 0; k < y.length; k++) {
			//if overlapping with another element
			if (((xPos >= x[k] && xPos < x[k]+labels[k].length+2)
				|| (xPos < x[k] && xPos+doc['ensemble_middle.txt'].length+2 > x[k]))
				&& yPos == y[k]){
				//
				yPos++;
				// we reinit k because we changed pos
				k=-1;
			}
		}
		// Add the x and y coordinates and text label to the arrays
		x.push(xPos);
		y.push(yPos);
		labels.push(doc['ensemble_middle.txt']);
		//add the rectangle onto the graph
		addToGraph(xPos, yPos, doc);
	}

	//add events
	addEventsColor("tr.content_row .content", ["list_element", "id_element"], ["#fff", "#fff"], ["#457B9D", "#1D3557"]);
	addEventsColor("tr.content_row .horizontal", ["id_ensemble"], ["#000"], ["#FFD166"]);
}

function addToGraph(xPos, yPos, doc){
	const rectangle = document.createElement('div');
	rectangle.className = 'rectangle';
	rectangle.setAttribute('ensemble_id', doc['id']);
	rectangle.style.left = `${(xPos) * size_letter_w}px`;
	rectangle.style.top = `${(yPos) * size_letter_h}px`;
	rectangle.style.height = `${size_letter_h}px`;
	rectangle.style.width = `${(doc['ensemble_middle.txt'].length+2)*size_letter_w-7}px`;
	rectangle.innerHTML = textToTable(doc);
	graph_timeline.appendChild(rectangle);
	//event for displaying ensemble on click
	rectangle.addEventListener('click', function() {
		getEnsemble(doc['id']);
	});
}

function textToTable(doc, el, id) {
	var text = doc['ensemble_middle.txt'];
	var el = doc['ensemble_left.id'];
	var id = doc['ensemble_middle.id'];
	var elements = doc['ensemble_middle.elements'];
	// Create a new HTML table element
	var table = document.createElement('table');
	// Create a new row element
	var top_row = document.createElement('tr');
	var bottom_row = document.createElement('tr');
	var cell_top_row = document.createElement('td');
	cell_top_row.className = 'vertical';
	top_row.appendChild(cell_top_row);
	var cell_bottom_row = document.createElement('td');
	cell_bottom_row.className = 'vertical';
	bottom_row.appendChild(cell_bottom_row);
	//we add a cell on the left
	var row = document.createElement('tr');
	row.className = 'content_row';
	var cell_left = document.createElement('td');
	//cell_left.innerHTML = el;
	cell_left.setAttribute('id_ensemble', el);
	cell_left.className = 'horizontal';
	row.appendChild(cell_left);
	//
	var i_elements = 0;
	var counter_text = 0;
	// Loop through each character in the text string
	for (var i = 0; i < text.length; i++) {
		if(counter_text >= elements[i_elements]['txt'].length){
			counter_text = 0;
			i_elements++;
		}
		//we add a cell on empty top and bottom rows
		var cell_top_row = document.createElement('td');
		cell_top_row.className = 'vertical';
		top_row.appendChild(cell_top_row);
		var cell_bottom_row = document.createElement('td');
		cell_bottom_row.className = 'vertical';
		bottom_row.appendChild(cell_bottom_row);
		// Create a new cell element
		if(counter_text == 0){
			var cell = document.createElement('td');
			cell.setAttribute('colspan', elements[i_elements]['txt'].length);
			cell.setAttribute('id_element', elements[i_elements]['id']);
			cell.setAttribute('list_element', elements[i_elements]['list']);
			cell.className = 'content';
			cell.innerHTML = elements[i_elements]['txt'].replace(/ /g, '&nbsp;');
			row.appendChild(cell);
		}
		//
		counter_text++;
	}
	//
	cell_top_row = document.createElement('td');
	cell_top_row.className = 'vertical';
	top_row.appendChild(cell_top_row);
	cell_bottom_row = document.createElement('td');
	cell_bottom_row.className = 'vertical';
	bottom_row.appendChild(cell_bottom_row);
	//we add a cell on the right
	var cell_right = document.createElement('td');
	//cell_right.innerHTML = id;
	cell_right.setAttribute('id_ensemble', id);
	cell_right.className = 'horizontal';
	row.appendChild(cell_right);
	// Append the row to the table
	table.appendChild(top_row);
	table.appendChild(row);
	table.appendChild(bottom_row);
	// Return the completed HTML table
	return table.outerHTML;
}

function addEventsColor(selector, attributparam, color_change, background_color_change){
	// Get all elements with class "block"
	const blocks = document.querySelectorAll(selector);
	if(blocks.length > 0) {
		const background_color_init = blocks[0].style.backgroundColor;
		const color_init = blocks[0].style.color;
		// Add mouseover event listener to each block
		blocks.forEach((block) => {
			block.addEventListener("mouseover", (event) => {
				for(let i=0; i<attributparam.length; i++){
					// Get the id value of the hovered block
					const attribut = event.target.getAttribute(attributparam[i]);
					// Find all blocks with the same id and change their background color
					const matchingBlocks = document.querySelectorAll("["+attributparam[i]+`="${attribut}"]`);
					matchingBlocks.forEach((matchingBlock) => {
						matchingBlock.style.backgroundColor = background_color_change[i];
						matchingBlock.style.color = color_change[i];
					});
				}
			});
			// Add mouseout event listener to reset background color
			block.addEventListener("mouseout", (event) => {
				blocks.forEach((block) => {
					block.style.backgroundColor = background_color_init;
					block.style.color = color_init;
				});
			});
		});
	}
}
