const container_cls = document.getElementById('cls-container');

function display_cls(ccs) {
	var elements_ensemble_html = document.querySelectorAll('.block_ensemble_horizontal');
	container_cls.innerHTML = '';
	//display lines
	elements_ensemble_html.forEach((item, index) => {
		// Create a new element
		const element = document.createElement('div');
		
		const elementRect = item.getBoundingClientRect();

		element.className = "cls_line";
		element.setAttribute('list', item.getAttribute('list'));

		element.style.left = item.style.left;
		element.style.width = elementRect.width + 'px';

		// Add the element to the container
		container_cls.appendChild(element);
	});
	//
	var cls_lines_html = document.querySelectorAll('.cls_line');
	//display cls
	// Create an SVG element
	const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
	cls_lines_html.forEach((cl_line_cause, index_cause) => {
		ccs.forEach((cc, index) => {
			var cl = cc[0];//we take only one on same family of cls to avoid duplicate displays
			if(cl_line_cause.getAttribute('list') == cl['list_cause']) {
				cls_lines_html.forEach((cl_line_consequence, index_consequence) => {
					if(cl_line_consequence.getAttribute('list') == cl['list_consequence'] && index_cause < index_consequence) {
						// Get the positions of the two blocks
						const lineRectCause = cl_line_cause.getBoundingClientRect();
						const lineRectConsequence = cl_line_consequence.getBoundingClientRect();
						const containerRect = container_cls.getBoundingClientRect();

						// Create a line element in SVG
						const top_position_x = ((lineRectCause.left - containerRect.left + lineRectCause.width / 2) + (lineRectConsequence.left - containerRect.left + lineRectConsequence.width / 2)) / 2;
						const top_position_y = lineRectCause.top - containerRect.top + lineRectCause.height + containerRect.height / 2;
						const line_cause = document.createElementNS('http://www.w3.org/2000/svg', 'line');
						line_cause.setAttribute('x1', lineRectCause.left - containerRect.left + lineRectCause.width / 2);
						line_cause.setAttribute('y1', lineRectCause.top - containerRect.top + lineRectCause.height);
						line_cause.setAttribute('x2', top_position_x);
						line_cause.setAttribute('y2', top_position_y);
						line_cause.setAttribute('stroke', 'white'); // Set line color
						svg.appendChild(line_cause); // Add the line to the SVG element
						//
						const line_consequence = document.createElementNS('http://www.w3.org/2000/svg', 'line');
						line_consequence.setAttribute('x1', lineRectConsequence.left - containerRect.left + lineRectConsequence.width / 2);
						line_consequence.setAttribute('y1', lineRectConsequence.top - containerRect.top + lineRectConsequence.height);
						line_consequence.setAttribute('x2', top_position_x);
						line_consequence.setAttribute('y2', top_position_y);
						line_consequence.setAttribute('stroke', '#aaa'); // Set line color
						svg.appendChild(line_consequence); // Add the line to the SVG element
						
						//adding a circle
						const circle = document.createElement('div');
						circle.className = 'circle_cl';
						circle.style.left = top_position_x - 6 + 'px';
						circle.style.top = top_position_y - 6 + 'px';
						container_cls.appendChild(circle);
						
						//event for displaying ratios of all cls that are on same cause/consequence
						circle.addEventListener('click', function() {
							display_ratios(cc);
						});
					}
				});
			}
		});
	});
	container_cls.appendChild(svg);
}