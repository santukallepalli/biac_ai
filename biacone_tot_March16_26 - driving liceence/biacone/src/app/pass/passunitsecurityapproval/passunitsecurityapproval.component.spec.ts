import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassunitsecurityapprovalComponent } from './passunitsecurityapproval.component';

describe('PassunitsecurityapprovalComponent', () => {
  let component: PassunitsecurityapprovalComponent;
  let fixture: ComponentFixture<PassunitsecurityapprovalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassunitsecurityapprovalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassunitsecurityapprovalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
